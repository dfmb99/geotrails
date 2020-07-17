import {Button, Carousel, Form} from 'react-bootstrap';
import React, {CSSProperties, FC, useCallback, useEffect, useRef, useState} from 'react';
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import GeneralServices from "../../../src/services/GeneralServices.json";
import {Path, Message, User} from "../../http/httpTypes";
import "./AddPath.css";
import {
    addFav,
    addPathPic,
    getPath, getUsersFav,
    postPath,
    removeFav,
    updatePath,
    weather
} from "../../http/http";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";
import Map from '../../utils/Map/Map'
import {
    Avatar,
    Chip,
    Dialog,
    DialogActions,
    DialogContent,
    DialogTitle,
    Switch,
    TextField,
    Tooltip
} from "@material-ui/core";
import {ISlides} from "../Homepage/Homepage";
import Reorder, {reorder} from 'react-reorder'
import Moment from 'react-moment';
import {GrCircleQuestion} from 'react-icons/gr';
import {
    TiWeatherCloudy,
    TiWeatherNight,
    TiWeatherPartlySunny,
    TiWeatherShower,
    TiWeatherSnow,
    TiWeatherStormy,
    TiWeatherSunny
} from "react-icons/ti";

import Comments from "../Comments/Comments";
import {MdFavorite, MdFavoriteBorder, MdMyLocation} from "react-icons/md";
import Lightbox from "react-image-lightbox";

interface IProps extends StateProps, RouteComponentProps<any> {
}

export interface IWeather {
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

    const id = props.match.params.id
    let latRef: any = useRef()
    let lngRef: any = useRef()
    const [path, setPath] = useState<Path>({
        id: 0, owner: props.user, title: "", topics: [],
        points: [], diff: 0, euclidean: 0, messages: [], riskZones: [], favourite: false,
        completed:[]
    })
    const [pics, setPics] = useState<FileList | null>(null);
    const [temp, setTemp] = useState<IWeather>({temp: 0, humidity: 0, uvi: 0, wind: 0});
    const [forecast, setForecast] = useState<any>([])
    const [forecastIcon, setForecastIcon] = useState<any>([])
    const [openWeather, setOpenWeather] = useState<boolean>(false)
    const [editPath, setEditPath] = useState<boolean>(false)
    const [danger, setDanger] = useState<boolean>(false);
    const [showLatLng, setShowLatLng] = useState<boolean>(false)
    const [open, setOpen] = useState<boolean>(false)
    const [index, setIndex] = useState<number>(0)
    const [page, setPage] = useState<number>(0)
    const [size, setSize] = useState<number>(10)
    const [favDialog, setFavDialog] = useState<boolean>(false)
    const [favUsers, setFavUsers] = useState<User[]>([])

    const today = new Date()



    useEffect(() => {
        if (id !== undefined && props.token !== '') {
            getPath(props.token, id, props.idiom.idiom).then(
                response => {
                    let p: Path = response.data
                    setPath({...path, ...p})
                    console.log(response.data)
                }
            );
        }
    }, [props.token])


    useEffect(() => {
        if (id === undefined)
            setEditPath(true)
    })


    const handleClick = (event: any) => {
        if (id === undefined) {
            let newPoint = new google.maps.LatLng(event.latLng.lat(), event.latLng.lng())
            console.log(newPoint)
            if (!danger) {
                if (path.points.length < 26) {
                    setPath({
                        ...path,
                        points: [...path.points, {title: "", text: "", point: newPoint}]
                    });
                } else
                    props.setFeedback({isOpen: true, type: "warning", message: props.idiom.path.maxed})
            } else {
                setPath({
                    ...path,
                    riskZones: [...path.riskZones, {title: "", text: "", point: newPoint}]
                });
            }
        }
    }


    const handleMarker = (index: number) => {
        if (id === undefined || editPath) {
            path.points.splice(index, 1)
            setPath({...path, points: path.points})
        }
    }


    const handleDangerMarker = (index: number) => {
        if (id === undefined) {
            path.riskZones.splice(index, 1);
            setPath({...path, riskZones: path.riskZones})
        }
    }


    const markerCallbackFunction = useCallback(
        (callbackInfo: any, distance: number) => {
            if (callbackInfo !== path.points) {
                setPath({...path, points: callbackInfo})
                if(id === undefined )
                    setPath({...path, euclidean: distance*0.001})
            }
            else if(distance !== -1 && id === undefined ) {
                setPath({...path, euclidean: distance*0.001})
            }
        }, [path]
    )

    const dangerMarkerCallbackFunction = useCallback(
        (callbackInfo: any) => {
            if (callbackInfo !== path.riskZones) {
                setPath({...path, riskZones: callbackInfo})
            }
        }, [path]
    )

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
        setEditPath(false)
    }


    const handleTopic = (event: any) => {
        if (event.key === 'Enter') {
            const val = event.target.value
            if (val !== '') {
                setPath({...path, topics: [...path.topics, val]})
                event.target.value = ''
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


    const reorderHandler = (event: any, previousIndex: number, nextIndex: number, fromId: number, toId: number) => {
        setPath({...path, points: reorder(path.points, previousIndex, nextIndex)})
      //  getDistance()
    }

    const weatherHandler = () => {
        if (!openWeather)
            getWeather()
        setOpenWeather(!openWeather)
    }


    const getWeather = () => {
        if (id !== undefined && props.token !== '') {
            weather(path.points[0].point).then(
                response => {
                    setTemp({
                        temp: response.data.current.temp.toFixed(1),
                        humidity: response.data.current.humidity,
                        uvi: response.data.current.uvi.toFixed(1),
                        wind: response.data.current.wind_speed
                    })
                    let w = []
                    let ic = []
                    for (let i = 0; i < 7; i++) {
                        w[i] = response.data.daily[i].temp.min.toFixed(0)
                            + "º " + response.data.daily[i].temp.max.toFixed(0) + 'º'

                        ic[i] = getWeatherIcon(response.data.daily[i].weather[0].id)
                    }
                    setForecast(w)
                    setForecastIcon(ic)
                }
            );
        }
    }


    const getWeatherIcon = (weather: number) => {
        let date = new Date()
        if (weather === 800) {
            if (date.getHours() > 7 && date.getHours() < 20) {
                return <TiWeatherSunny style={{color: "#fdcc42"}} className='weather-icon'/>
            } else {
                return <TiWeatherNight style={{color: "midnightblue"}} className='weather-icon'/>
            }
        } else if (weather === 801)
            return <TiWeatherPartlySunny className='weather-icon'/>
        else if (weather > 800 || (weather > 700 && weather < 782))
            return <TiWeatherCloudy className='weather-icon'/>
        else if (weather >= 600 && weather < 623)
            return <TiWeatherSnow className='weather-icon'/>
        else if (weather >= 300 && weather < 532)
            return <TiWeatherShower className='weather-icon'/>
        else
            return <TiWeatherStormy className='weather-icon'/>
    }


    const callbackComments = useCallback(
        (callbackInfo: Message[]) => {
            setPath({
                ...path,
                messages: callbackInfo
            })
        }, [path])


    const dangerPoint = () => {
        setDanger(!danger)
    }

    const showLatLngFunction = () => {
        setShowLatLng(!showLatLng)
    }

    const editable = () => {
        if (path.owner === props.user || props.role > 2)
            setEditPath(true)
        else
            setEditPath(false)
    }


    const update = () => {
        if (props.token !== '' && id !== undefined)
            updatePath(props.token, path, props.idiom.idiom).then(
                response => {
                    props.setFeedback({type: "success", isOpen: true, message: props.idiom.paths.updated})
                }
            );
        setEditPath(false)
    }


    const addFavorite = (id: number) => {
        if (props.token !== '')
            addFav(props.token, props.user, id, props.idiom.idiom).then(
                response => {
                    setPath({...path, favourite: true})
                    props.setFeedback({type: "success", isOpen: true, message: props.idiom.path.addFav})
                },
                err => {
                }
            )
    }


    const delFavorite = (id: number) => {
        if (props.token !== '')
            removeFav(props.token, props.user, id, props.idiom.idiom).then(
                response => {
                    setPath({...path, favourite: false})
                    props.setFeedback({type: "success", isOpen: true, message: props.idiom.path.delFav})
                },
                err => {
                }
            )
    }

    const getFavourites = () =>{
        if(props.token !== '' && id !== undefined)
            getUsersFav(props.token, path.id, page, size, props.idiom.idiom).then(
                response =>{
                    setFavDialog(true)
                    let u = favUsers
                    let newU = response.data.content
                    for(let i = 0; i< newU.length; i++){
                        u[u.length] = newU[i]
                    }
                    setFavUsers(u)
                    setPage(page+1)
                    console.log(response.data)
                }
            )
    }



    const addPoint = () => {
        let lat = latRef.value
        let lng = lngRef.value
        if (lat > 90 || lat < -90 || lng > 180 || lng < -180) {
            alert(props.idiom.idiom === 'pt' ? `Valores válidos: 90 > latitude > -90 e 180 > longitude > -180` : 'Valid values: 90 > latitude > -90 e 180 > longitude > -180')
        } else {
            if (danger)
                setPath({
                    ...path,
                    riskZones: [...path.riskZones, {title: "", text: "", point: new google.maps.LatLng(lat, lng)}]
                })
            else
                setPath({
                    ...path,
                    points: [...path.points, {
                        title: "",
                        text: "",
                        point: new google.maps.LatLng(latRef.value, lngRef.value)
                    }]
                })
            lngRef.value = ''
            latRef.value = ''
        }
    }

    return (
        <div className="add-path-wrapper">
            <Form>
                {id !== undefined ?
                    <div className='path-header'>
                        {editPath && path.owner === props.user ?
                            <Form.Group controlId={TITLE}>
                                <Form.Label>{props.idiom.path.title}</Form.Label>
                                <Form.Control type="title"
                                              value={path.title}
                                              onChange={(event: any) => checkValidity(event)}
                                />
                            </Form.Group>
                            :
                            <h4 className='title-wrapper'>{path.title}</h4>
                        }
                        <Button className='weather-button' variant='light'
                                onClick={weatherHandler}>{openWeather ? "Esconder"
                            :
                            props.idiom.weather.getWeather}</Button>

                        {path.owner === props.user || props.role > 2 ?
                            <Button className='weather-button' variant='light'
                                    onClick={editable}>{props.idiom.path.edit}</Button>
                            :
                            null}
                        <Button className='fav-button' variant='light'>
                            {!path.favourite ?
                                <MdFavoriteBorder className='icon-button' style={{color: "black"}}
                                                  onClick={() => addFavorite(path.id)}/>
                                :
                                <MdFavorite className='icon-button' style={{color: "red"}}
                                            onClick={() => delFavorite(path.id)}/>
                            }
                        </Button>
                    </div>
                    :
                    <Form.Group controlId={TITLE}>
                        <Form.Label>{props.idiom.path.title}</Form.Label>
                        <Form.Control type="title"
                                      placeholder={props.idiom.path.titleBar}
                                      onChange={(event: any) => checkValidity(event)}
                        />
                    </Form.Group>
                }
                <div className='weather-wrapper'>
                    {(forecast !== [] && openWeather) ?
                        <>
                            <h5>{props.idiom.weather.now}</h5>
                            <p className='row'>
                                <div className='weather-extra-one'>
                                    <p/><br/>
                                    <span> {forecastIcon[0]} </span><p/>
                                    <p> {temp.temp}º </p>
                                </div>
                                <div className='weather-extra-two'>
                                    <br/>
                                    <b>{props.idiom.weather.humidity}: </b>{temp.humidity}%<br/>
                                    <b>{props.idiom.weather.uvi}: </b>{temp.uvi}<br/>
                                    <b>{props.idiom.weather.wind}: </b>{temp.wind} Km/h<p/>
                                </div>
                            </p>
                            <br/>
                            <b>{props.idiom.weather.forecast}: </b><p/>
                            <div className='week-weather-wrapper'>
                                {forecast.map((i: string, index: number) => (
                                    <div className='week-weather'>
                                        <Moment add={{days: index}} format="DD-MM-YYYY">{today}</Moment><p/>
                                        <span> {forecastIcon[index]} </span><p/>
                                        <span className='min-temp'
                                              style={{"color": "dodgerblue"}}> {i.split(' ')[0] + ' '} </span>
                                        <span style={{"color": "white"}}>-</span>
                                        <b className='max-temp'
                                           style={{"color": "firebrick"}}> {' ' + i.split(' ')[1]} </b>
                                    </div>
                                ))}
                            </div>
                        </>
                        : null}
                </div>
                {id !== undefined ?
                    <p className='intro-text-wrapper'>{props.idiom.path.mapText}</p>
                    :
                    <>
                        <p className='intro-text-wrapper'>{props.idiom.path.text}</p>
                        <Form.Group>
                            <Form.Label>{props.idiom.path.dangerPoint}</Form.Label>
                            <Switch onChange={dangerPoint}/>
                            <span>{props.idiom.path.showLatLng}</span>
                            <Switch onChange={showLatLngFunction}/>
                            <Tooltip title={props.idiom.path.helpInfo} leaveDelay ={2000} placement={'bottom-start'}>
                                <Button style={{marginLeft:"85vw", outline:"none", border:"none",background:"transparent"}} disabled>
                                    <GrCircleQuestion style={{width: "4vw", height:"4vh"}}/>
                                </Button>
                            </Tooltip>
                            <br/>
                            {
                                showLatLng &&
                                <div className='text-fields-lat-lng'>
                                    <TextField inputRef={el => latRef = el} type='number' placeholder='Latitude'/>
                                    <TextField inputRef={el => lngRef = el} type='number' placeholder='Longitude'/>
                                    <Button onClick={addPoint} className='save-button'>{props.idiom.path.save}</Button>
                                </div>
                            }
                        </Form.Group>
                    </>
                }
                <Map markers={path.points} dangerMarkers={path.riskZones} dangerMarkerHandler={handleDangerMarker}
                     googleMapURL={GeneralServices.apiKeys.mapsJs} onClick={handleClick}
                     containerElement={<div
                         style={{height: `80vh`, width: '100%', margin: '0 auto', border: '1.5vh solid #3e8e41'}}/>}
                     markerHandler={handleMarker}
                     mapElement={<div style={{height: `100%`}}/>} loadingElement={<div style={{height: `100%`}}/>}
                     callback={markerCallbackFunction} dangerCallback={dangerMarkerCallbackFunction}
                     editPath={editPath} {...props} />
                <b>{props.idiom.path.distance}: {path.euclidean.toFixed(2)} km</b>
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
                                  disabled={!editPath}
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
                                  disabled={!editPath}
                                  value={path.id !== undefined ? path.description : undefined}>
                    </Form.Control>
                </Form.Group>
                <Form.Row>
                    <Form.Group controlId={DIFFICULTY} style={{"width": "15%"}}>
                        <Form.Label>{props.idiom.path.difficulty}</Form.Label>
                        <Form.Control as="select" value={path.id !== undefined ? path.diff : undefined}
                                      disabled={!editPath}
                                      onChange={(event: any) => checkValidity(event)}>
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
                <Button className='add-path-confirm-button' onClick={update}
                        hidden={id === undefined || !editPath}>
                    {props.idiom.path.save}
                </Button>
                <Button className='add-path-confirm-button' onClick={submit} hidden={id !== undefined}>
                    {props.idiom.path.submit}
                </Button>
                <Button className='add-path-cancel-button' onClick={cancel}
                        hidden={id !== undefined && !editPath}>
                    {props.idiom.path.cancel}
                </Button>
            </div>
            {id !== undefined ?
                <p className="open-pics-wrapper" onClick={() => setOpen(true)}>{props.idiom.path.openPics}</p>
            :null}
            {id !== undefined ?
                <Comments path={id} {...props} callback={callbackComments}/>
                : null}
            {open && path.photos !== undefined &&
            <Lightbox mainSrc={path.photos[index]} onCloseRequest={() => setOpen(false)}
                      nextSrc={path.photos[(index + 1) % path.photos.length]}
                      prevSrc={path.photos[(index + path.photos.length - 1) % path.photos.length]}
                      onMovePrevRequest={() => setIndex((index + path.photos!.length - 1) % path.photos!.length)}
                      onMoveNextRequest={() => setIndex((index + 1) % path.photos!.length)}/>
            }



            <Dialog open={favDialog} keepMounted onClose={() => setFavDialog(false)} className='fav-dialog-wrapper'>
                <DialogTitle>Favoritos</ DialogTitle>
                <DialogContent style={{ marginTop:"1vh"}} className='fav-dialog-content-wrapper'>
                    {favUsers.map((user:User, i:number) =>(
                        <>
                            <Avatar src={user.photo} className='fav-dialog-avatar-wrapper' />
                            <div>
                                <b> {user.username}  </b><p/>
                                <span>{user.name}</span>
                            </div>
                        </>
                    ))}
                    <Button onClick={getFavourites}>mostrar mais...</Button>

                </DialogContent>
                <DialogActions>
                    <Button  style={{backgroundColor: "#3e8e41"}}
                            onClick={() => setFavDialog(false)}>{props.idiom.leaderboard.close}</Button>
                </DialogActions>
            </Dialog>


        </div>
    );
}

export default connect(stateToProps, feedbackToProps)(AddPath);
