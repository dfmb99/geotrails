import {Button, Carousel, Form} from 'react-bootstrap';
import React, {CSSProperties, FC, useEffect, useState} from 'react';
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import GeneralServices from "../../../src/services/GeneralServices.json";
import {Comments, Path} from "../../http/httpTypes";
import "./AddPath.css";
import {addComment, addPathPic, getPath, postPath, weather} from "../../http/http";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";
import Map from './../../utils/Map'
import {Chip} from "@material-ui/core";
import {ISlides} from "../Homepage/Homepage";
import Reorder, {reorder} from 'react-reorder'
import Moment from 'react-moment';
import { Comment, Header, Form as FormSem, Button  as ButtonSem} from 'semantic-ui-react';

import {
    TiWeatherCloudy, TiWeatherNight, TiWeatherShower,
    TiWeatherSnow,
    TiWeatherStormy,
    TiWeatherSunny
} from "react-icons/ti";
import {MdAccountBox} from "react-icons/md";

interface IProps extends StateProps, RouteComponentProps<any> {
}

export interface IWeather{
    temp: number
    humidity: number
    uvi: number
    wind: number
}

const ChipStyle: CSSProperties = {
    margin: '1.2vh 0.5vh',
    backgroundColor: 'white',
    border: 'solid',
    borderWidth: '1px',
    color: '#3e8e41'
}

const AddPath: FC<IProps> = (props) => {
    const TITLE = "TITLE_GROUP"
    const DESCRIPTION = "DESCRIPTION_GROUP"
    const TOPICS = "TOPICS_GROUP"
    const DIFFICULTY = "DIFFICULTY_GROUP"
    const COMMENTS = "COMMENTS_GROUP"

    const id = props.match.params.id;

    const [path, setPath] = useState<Path>({id: 0, owner: props.user, title: "", topics: [], points: [], diff: 0, euclidean: 0 })
    const [pics, setPics] = useState<FileList | null>(null);
    const [temp, setTemp] = useState<IWeather>({temp:0, humidity:0,uvi:0, wind:0});
    const [comments,setComments] = useState<Comments[]>([]);
    const [slides, setSlides] = useState<ISlides>({
            indicator: true,
            interval: 3000,
            controls: false,
            fade: true,
            loop: true
        }
    )
    const [forecast, setForecast] = useState<any>([])
    const [forecastIcon, setForecastIcon] = useState<any>([])
    const [openWeather, setOpenWeather] = useState<boolean>(false)
    const today = new Date()

    useEffect(() => {
        if (id !== undefined && props.token !== '') {
            getPath(props.token, id, props.idiom.idiom).then(
                response => {
                    setPath(response.data);
                }
            );
        }
    }, [props.token])



    const handleClick = (event: any) => {
        let distance = 0;
        let newPoint = new google.maps.LatLng(event.latLng.lat(), event.latLng.lng())
        if (id === undefined) {
            if (path.points.length < 51) {
                if(path.points.length>0){
                    distance = window.google.maps.geometry.spherical.computeDistanceBetween(
                        path.points[path.points.length-1],
                        newPoint
                    )}
                setPath({
                    ...path,
                    points: [...path.points, newPoint], euclidean: (path.euclidean + distance)*0.001
                });
            } else
                props.setFeedback({isOpen: true, type: "warning", message: props.idiom.path.maxed})
        }

    }

    const handleMarker = (index: number) => {
        if (id === undefined) {
            path.points.splice(index, 1);
            setPath({...path, points: path.points})
            getDistance()
        }
    }

    const checkValidity = (event: any) => {
        event.preventDefault()
        event.stopPropagation()
        const input = event.currentTarget
        const value = input.value
        const id = input.id
        setPath({...path, owner: props.user})
        switch (id) {
            case TITLE:
                setPath({...path, title: value as string})
                break;
            case DESCRIPTION:
                setPath({...path, description: value as string})
                break;
            case DIFFICULTY:
                setPath({...path, diff: value as number})
                break;
        }
    }

    const submit = () => {
        if (path.title === '') {
            props.setFeedback({isOpen: true, type: "warning", message: props.idiom.path.titleEmpty})
        } else if (path.points.length < 2) {
            props.setFeedback({isOpen: true, type: "warning", message: props.idiom.path.pointsEmpty})
        } else if (path.topics.length === 0) {
            props.setFeedback({isOpen: true, type: "warning", message: props.idiom.path.topicsEmpty})
        } else {
            getDistance()
                postPath(props.token, path, props.idiom.idiom).then(
                response => {
                    if (pics !== null) {
                        const data = new FormData();
                        for (let i = 0; i < pics.length; i++) {
                            data.append(`files`, pics[i]);
                        }
                        addPathPic(props.token, response.data.id, data, props.idiom.idiom).then(
                            response => {
                            },
                            err => {
                            }
                        )
                    }
                    props.setFeedback({isOpen: true, type: "success", message: props.idiom.path.pathCreated})
                    cancel()
                },
                err => {
                }
            )
        }
    }


    const cancel = () => {
        props.history.push(GeneralServices.paths.paths)
    }

    const handleTopic = (event: any) => {
        if (event.key === 'Enter') {
            const val = event.target.value
            if(val !== '') {
                setPath({...path, topics: [...path.topics, val]})
                event.target.value = ''
            }
        }
    }
    const handleComment = (event : any) =>{
        if (event.key === 'Enter') {
            const val = event.target.value
            if(val !== '') {
                const val = event.target.value
                if(val !== '')
                    addComment(props.token,props.idiom.idiom,val).then(
                        response=>{
                            setComments([...comments, response.data])
                        },
                        err=>{

                        }
                    )
                event.target.value = '';
            }
        }
    }

    const deleteTopic = (index: number) => {
        if (id === undefined) {
            path.topics.splice(index, 1)
            setPath({...path, topics: path.topics})
        }
    }

    const addPic = (event: any) => {
        setPics(event.target.files);
    }
    const submitComment = (event: any) =>{
        const val = event.target.value
        if(val !== '') {
            addComment(props.token,props.idiom.idiom,val).then(
                response=>{
                    setComments([...comments, response.data])
                },
                err=>{

                }
            )
            event.target.value = '';
        }
    }


    const reorderHandler = (event: any, previousIndex: number, nextIndex: number, fromId: number, toId: number) => {
        setPath({...path, points: reorder(path.points, previousIndex, nextIndex)})
        getDistance()
    }

    const getDistance = () => {
        let distance = 0;
        let i;
        for(i = 0; i<path.points.length-1; i++) {
            distance = distance + window.google.maps.geometry.spherical.computeDistanceBetween(
                path.points[i],
                path.points[i + 1]
            )
        }
        console.log((distance*0.001))
        setPath({...path, euclidean: distance*0.001})
    }

    const weatherHandler = () => {
        if(!openWeather)
            getWeather()

        setOpenWeather(!openWeather)

    }

    const getWeather =() => {
        if (id !== undefined && props.token !== '') {
            weather(path.points).then(
                response => {
                    console.log(response.data);
                    setTemp({temp: response.data.current.temp.toFixed(1),
                                    humidity: response.data.current.humidity,
                                    uvi:response.data.current.uvi,
                                    wind:response.data.current.wind_speed})
                    let w = []
                    let ic = []
                    for(let i = 0; i<7; i++) {
                        w[i] = response.data.daily[i].temp.min.toFixed(0)
                            + "º " + response.data.daily[i].temp.max.toFixed(0) + 'º'

                        ic[i] =  getWeatherIcon( response.data.daily[i].weather[0].id)
                    }
                    setForecast(w)
                    setForecastIcon(ic)
                }
            );
        }
    }

    const getWeatherIcon = (weather: number) =>{

        let date = new Date()

        if(weather === 800) {
            if (date.getHours() > 7 && date.getHours() < 20 ) {
                return <TiWeatherSunny className='weather-icon'/>
            }
            else {
                return <TiWeatherNight className='weather-icon'/>
            }
        }
        else if(weather > 800 || (weather > 700 && weather < 782)) {
            return <TiWeatherCloudy className='weather-icon'/>
        }
        else if(weather>=600 && weather <623) {
            return <TiWeatherSnow className='weather-icon'/>
        }
        else if(weather>=300 && weather <532) {
            return <TiWeatherShower className='weather-icon'/>
        }
        else {
            return <TiWeatherStormy className='weather-icon'/>
        }
    }

    return (
        <div className="add-path-wrapper">

            <Form>
                <Form.Group controlId={TITLE}>
                    <Form.Label>{props.idiom.path.title}</Form.Label>
                    <Form.Control type="title" value={id !== undefined ? path.title : undefined}
                                  placeholder={props.idiom.path.titleBar}
                                  onChange={(event: any) => checkValidity(event)}
                                  disabled={id !== undefined}/>
                </Form.Group>

                <div className='weather-wrapper' >
                    {(forecast !== undefined  && openWeather) ?
                    <>
                       <p/>
                       <h5>Agora</h5>
                        <p className='row'>
                        <div className='weather-extra-one'>
                            <p/><br/>
                            <span> {forecastIcon[0]} </span><p/>
                            <p> {temp.temp}º </p>

                        </div>

                        <div className='weather-extra-two' >
                            <br/>
                            <b>Humidade: </b>{temp.humidity}%<br/>
                            <b>Índice UV: </b>{temp.uvi}<br/>
                            <b>Vento: </b>{temp.wind} Km/h<p/>

                        </div>
                        </p><br/>
                        <b>Próximos Dias: </b><p/>
                        <div className='week-weather-wrapper'>
                            {forecast.map((i: string, index: number) => (
                                <div className='week-weather'>
                                    <Moment  add={ {days:index} } format="DD-MM-YYYY">{today}</Moment><p/>
                                    <span > {forecastIcon[index]} </span><p/>
                                    <span className='min-temp' style={{"color": "dodgerblue"}}> {i.split(' ')[0]+' '} </span>
                                    <span style={{"color": "white"}}>-</span>
                                    <b className='max-temp' style={{"color": "firebrick"}}> {' '+i.split(' ')[1]} </b>

                                </div>
                            ))}
                        </div>
                    </>
                    : null}
                   <Button className='weather-button' onClick={weatherHandler}>Meteorologia Local</Button><p/>


                </div>

                <p className='intro-text-wrapper'>{props.idiom.path.text}</p>
                <Map markers={path.points} googleMapURL={GeneralServices.apiKeys.mapsJs} onClick={handleClick}
                     containerElement={<div
                         style={{height: `80vh`, width: '100%', margin: '0 auto', border: '1.5vh solid #3e8e41'}}/>}
                     markerHandler={handleMarker}
                     mapElement={<div style={{height: `100%`}}/>} loadingElement={<div style={{height: `100%`}}/>}
                />

                <b>Distância: </b>
                {path.euclidean !== undefined ?
                    <>
                    <b>{path.euclidean.toFixed(2)} km</b>
                    </>
                    :null}
                {id === undefined && path.points.length > 0 ?
                    <div className='point-reorder'>
                        <p>{props.idiom.path.reorder}</p>
                        <Reorder reorderId="my-list" onReorder={reorderHandler}>
                            {path.points.map((p, index) => (
                                <p className='point-reorder-wrapper'>{props.idiom.path.marker + index}</p>
                            ))}
                        </Reorder>
                    </div>
                    : null}
                <Form.Group controlId={TOPICS}>
                    <Form.Label>{props.idiom.path.topics}</Form.Label>
                    <Form.Control style={{resize: 'none'}} placeholder={props.idiom.path.topicsBar}
                                  disabled={id !== undefined}
                                  onKeyPress={(event: any) => handleTopic(event)}
                                  onChange={(event: any) => checkValidity(event)}/>
                    <div>
                        <Chip style={{
                            margin: '1.2vh 0.5vh',
                            backgroundColor: 'white',
                            border: 'solid',
                            borderWidth: '1px', color: '#FFA500'
                        }} label={props.idiom.path.example}/>
                        {path.topics.map((t, index) => (
                            <Chip onDelete={() => deleteTopic(index)} style={ChipStyle} label={t}/>
                        ))}
                    </div>
                </Form.Group>
                <Form.Group controlId={DESCRIPTION}>
                    <Form.Label>{props.idiom.path.desc}</Form.Label>
                    <Form.Control as="textarea" rows={3} maxLength={500} style={{resize: 'none'}}
                                  placeholder={props.idiom.path.descBar}
                                  onChange={(event: any) => checkValidity(event)}
                                  disabled={id !== undefined}
                                  value={id !== undefined ? path.description : undefined}>
                    </Form.Control>
                </Form.Group>
                <Form.Row>
                    <Form.Group controlId={DIFFICULTY} style={{width: "15%"}}>
                        <Form.Label>{props.idiom.path.difficulty}</Form.Label>
                        <Form.Control as="select" value={id !== undefined ? path.diff : undefined}
                                      disabled={id !== undefined} onChange={(event: any) => checkValidity(event)}>
                            <option disabled selected hidden value={0}>{props.idiom.path.diffEmpty}</option>
                            <option value={1}>{props.idiom.path.diffEasy}</option>
                            <option value={2}>{props.idiom.path.diffMedium}</option>
                            <option value={3}>{props.idiom.path.diffHard}</option>
                        </Form.Control>
                    </Form.Group>
                    <Form.File id="customFile" accept="image/*" multiple style={{marginTop: "5vh", marginLeft: "4vh"}}
                               hidden={id !== undefined} onChange={(event: any) => addPic(event)}/>
                </Form.Row>
            </Form>
            <div className='add-path-buttons-wrapper'>
                <Button className='add-path-confirm-button' onClick={submit} hidden={id !== undefined}>
                    {props.idiom.path.submit}
                </Button>
                <Button className='add-path-cancel-button' onClick={cancel} hidden={id !== undefined}>
                    {props.idiom.path.cancel}
                </Button>
            </div>


            <div className="debugme">
                {(path.photos !== undefined) ?
                    <Carousel indicators={slides.indicator} interval={slides.interval}
                              controls={slides.controls} fade={slides.fade} wrap={slides.loop}>
                        {path.photos.map((p: string) => (
                            <Carousel.Item>
                                <div className='image-wrapper'>
                                    <img src={p} className='image'
                                         style={{display: "block", marginLeft: "auto", marginRight: "auto"}}
                                         alt="alternate"/>
                                </div>
                            </Carousel.Item>
                        ))}
                    </Carousel>
                    : null
                }
            </div>


                    <Comment.Group>
                        <Header as='h3' dividing>
                            Comentários
                        </Header>
                        {comments.map((c: Comments) => (
                        <Comment>
                            { c.profilePic === undefined ?
                                <MdAccountBox /> :
                                <Comment.Avatar src={c.profilePic}
                                />
                            }

                            <Comment.Content>
                                <Comment.Author as='a'>{c.owner}</Comment.Author>
                                <Comment.Metadata>
                                    <div>Today at 5:42PM</div>
                                </Comment.Metadata>
                                <Comment.Text>{c.text}</Comment.Text>
                                <Comment.Actions>
                                    <Comment.Action>Responde</Comment.Action>
                                </Comment.Actions>
                            </Comment.Content>
                        </Comment>
                        ))}
                        <FormSem reply >
                            <FormSem.TextArea onKeyPress={(event: any) => handleComment(event)}/>
                            <ButtonSem content={props.idiom.path.insertComment} onClick ={(event:any) =>submitComment}
                                       labelPosition='left' icon='edit' primary />
                        </FormSem>
                    </Comment.Group>

        </div>
    );
}

export default connect(stateToProps, feedbackToProps)(AddPath);
