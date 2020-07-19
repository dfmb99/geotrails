import {Button, Form} from 'react-bootstrap';
import React, {FC, useCallback, useEffect, useRef, useState} from 'react';
import {feedbackToProps, StateProps, stateToProps} from "../../../store/appStore";
import GeneralServices from "../../../../src/services/GeneralServices.json";
import Map from '../../../utils/Map/Map'
import {GeoPoint} from "../../../http/httpTypes";
import "./AddGeoPoint.css";
import {
    addGeopoint, addGeopointPic,
    deleteGeopoint, getGeopoint
} from "../../../http/http";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";

import {
    Switch,
    TextField,
    Tooltip
} from "@material-ui/core";
import {GrCircleQuestion} from 'react-icons/gr';

import Lightbox from "react-image-lightbox";
import {MdDelete} from "react-icons/md";




interface IProps extends StateProps, RouteComponentProps<any> {
}

const AddGeoPoint: FC<IProps> = (props) => {
    const TITLE = "TITLE_GROUP"
    const DESCRIPTION = "DESCRIPTION_GROUP"

    const TYPE_CONSTRUCTION = "CONSTRUCTION"
    const TYPE_ROCK = "ROCK"
    const TYPE_MINERAL = "MINERAL"
    const TYPE_FOSSIL = "FOSSIL"
    const TYPE_DINOSAUR = "DINOSAUR"

    const id = props.match.params.id
    let latRef: any = useRef()
    let lngRef: any = useRef()
    const [geopoint, setGeopoint] = useState<GeoPoint >({id: 0, title: "", photos: [], point: undefined, text: '', type:''})
    const [pics, setPics] = useState<FileList | null>(null)
    const [showLatLng, setShowLatLng] = useState<boolean>(false)
    const [open, setOpen] = useState<boolean>(false)
    const [index, setIndex] = useState<number>(0)

    useEffect(() => {
        if (props.token !== '' && id !== undefined ) {
            getGeopoint(props.token, id, props.idiom.idiom).then(
                response => {
                    let p: GeoPoint = response.data
                    setGeopoint({...geopoint, ...p})
                    console.log(response.data)
                }
            );
        }
        else if(props.token !== '' && id===undefined ) {
           setGeopoint( {id: 0, title: "", photos: [], point: undefined, text: '', type:''})
        }
    }, [props.token, id])



    const handleClick = (event: any) => {
        if (id === undefined) {
            let newPoint = new google.maps.LatLng(event.latLng.lat(), event.latLng.lng())
            setGeopoint({...geopoint, point: newPoint});
            console.log(newPoint)
        }
    }


    const pointCallbackFunction = useCallback(
        (callbackInfo: any) => {
            if (callbackInfo === "done") {
                props.setFeedback({isOpen: true, type: "success", message: 'ponto adicionado'})
            }
        }, [geopoint]
    )


    const checkValidity = (event: any) => {
        event.preventDefault()
        event.stopPropagation()
        const input = event.currentTarget
        const value = input.value
        const id = input.id

        switch (id) {
            case TITLE:
                setGeopoint({...geopoint, title: value as string})
                break;
            case DESCRIPTION:
                setGeopoint({...geopoint, text: value as string})
                break;
        }
    }

    const submit = () => {
        if (geopoint.title === '') {
            props.setFeedback({isOpen: true, type: "warning", message: props.idiom.path.titleEmpty})
        } else if (geopoint.point === undefined) {
            props.setFeedback({isOpen: true, type: "warning", message: 'selecione o geoponto'})
        }else if (geopoint.type === '') {
            props.setFeedback({isOpen: true, type: "warning", message: 'escolha um tipo'})
        } else {
            addGeopoint(props.token, geopoint, props.idiom.idiom).then(
                response => {
                    console.log(response.data)
                    if (pics !== null) {
                        for (let i = 0; i < pics.length; i++) {
                            const data = new FormData();
                            data.append(`files`, pics[i]);
                            postPic(data, response.data)
                        }
                    }
                    props.setFeedback({isOpen: true, type: "success", message: props.idiom.geopoints.created})
                    cancel()
                },
                err => {
                }
            )
        }
    }

    const setType = (t : string) =>{
        setGeopoint({...geopoint, type: t})
    }


    const cancel = () => {
        setGeopoint({id: 0, title: "", photos: [], point: undefined, text: '', type:''})
        setPics(null)
        setShowLatLng(false)
        setOpen(false)
        setIndex(0)
        props.history.push(GeneralServices.paths.geopoints)
    }

    const addPic = (event: any) => {
        alert(props.idiom.geopoints.maxPhoto)
        setPics(event.target.files)

    }

    const picHandler = () =>{
            if (pics !== null) {
                for (let i = 0; i < pics.length; i++) {
                    const data = new FormData();
                    data.append(`files`, pics[i]);
                    postPic(data, id)
                }
            }
    }

    const postPic = (data : FormData, id:number ) =>{
        if(props.token !== '')
             addGeopointPic(props.token, id, data, props.idiom.idiom).then(
                  response => {
                      console.log("foto adicionada")
                      props.setFeedback({isOpen: true, type: "success", message: props.idiom.geopoints.addedPic + id})
                      setPics(null)
                  },
                  err => {
                     console.log(err)
                  }
          )
    }


    const showLatLngFunction = () => {
        setShowLatLng(!showLatLng)
    }


    const addPoint = () => {
        let lat = latRef.value
        let lng = lngRef.value
        if (lat > 90 || lat < -90 || lng > 180 || lng < -180) {
            alert(props.idiom.idiom === 'pt' ? `Valores válidos: 90 > latitude > -90 e 180 > longitude > -180` : 'Valid values: 90 > latitude > -90 e 180 > longitude > -180')
        } else {
                setGeopoint({...geopoint, point:  new google.maps.LatLng(latRef.value, lngRef.value)})
            lngRef.value = ''
            latRef.value = ''
        }
    }

    const delGeopoint = () =>{
        if(props.token !== '')
            deleteGeopoint(props.token, id, props.idiom.idiom).then(
                response=>{
                    props.setFeedback({isOpen: true, type: "success", message: props.idiom.geopoints.deleted})
                    cancel()
                },
                err=>{
                    props.setFeedback({isOpen: true, type: "error", message: props.idiom.geopoint.error})
                }
            )
    }

    return (
        <div className="add-geopoint-wrapper">
            <Form>
                {id !== undefined ?
                    <div className='geopoint-header'>
                            <h4 className='geopoint-title-wrapper'>{geopoint.title}</h4>
                        {props.role > 2 ?
                            <Button className='delete-geopoint-button'
                                    onClick={delGeopoint}><MdDelete className='delete-geopoint-icon-button'/>
                            </Button>
                            : null}
                    </div>
                    :
                    <Form.Group controlId={TITLE}>
                        <Form.Label>{props.idiom.geopoints.title}</Form.Label>
                        <Form.Control type="title"
                                      placeholder={props.idiom.geopoints.titleBar}
                                      onChange={(event: any) => checkValidity(event)}
                        />
                    </Form.Group>
                }

                {id !== undefined ?
                    <p className='geopoint-intro-text-wrapper'>{props.idiom.geopoints.select}</p>
                    :
                    <>
                        <b>Tipo:</b><br/>
                        <Switch onChange={()=>setType(TYPE_CONSTRUCTION)} checked={geopoint.type === TYPE_CONSTRUCTION}/><span>{props.idiom.geopoints.construction}</span><br/>
                        <Switch onChange={()=>setType(TYPE_ROCK)} checked={geopoint.type === TYPE_ROCK}/><span>{props.idiom.geopoints.rock}</span><br/>
                        <Switch onChange={()=>setType(TYPE_MINERAL)} checked={geopoint.type === TYPE_MINERAL}/><span>{props.idiom.geopoints.mineral}</span><br/>
                        <Switch onChange={()=>setType(TYPE_FOSSIL)} checked={geopoint.type === TYPE_FOSSIL}/><span>{props.idiom.geopoints.fossil}</span><br/>
                        <Switch onChange={()=>setType(TYPE_DINOSAUR)} checked={geopoint.type === TYPE_DINOSAUR}/><span>{props.idiom.geopoints.dinosaur}</span><br/>


                        <p className='geopoint-intro-text-wrapper'>{props.idiom.geopoints.select}</p>
                        <Form.Group>
                            <Tooltip title={props.idiom.geopoints.helpInfo} leaveDelay ={2000} placement={'bottom-start'}>
                                <Button style={{marginLeft:"85vw", outline:"none", border:"none",background:"transparent"}} disabled>
                                    <GrCircleQuestion style={{width: "4vw", height:"4vh"}}/>
                                </Button>
                            </Tooltip>
                            <span>{props.idiom.path.showLatLng}</span>
                            <Switch onChange={showLatLngFunction}/>

                            <br/>
                            {
                                showLatLng &&
                                <div className='geopoint-text-fields-lat-lng'>
                                    <TextField inputRef={el => latRef = el} type='number' placeholder='Latitude'/>
                                    <TextField inputRef={el => lngRef = el} type='number' placeholder='Longitude'/>
                                    <Button onClick={addPoint} className='geopoint-save-button'>{props.idiom.path.save}</Button>
                                </div>
                            }
                        </Form.Group>

                    </>
                }
                <Map geopoint={geopoint} markers={[]}
                     dangerMarkers={[]} dangerMarkerHandler={undefined}
                     googleMapURL={GeneralServices.apiKeys.mapsJs} onClick={handleClick}
                     containerElement={
                         <div style={{height: `80vh`, width: '100%', margin: '0 auto', border: '1.5vh solid #3e8e41'}}/>}
                     markerHandler={undefined}
                     mapElement={<div style={{height: `100%`}}/>} loadingElement={<div style={{height: `100%`}}/>}
                     callback={undefined} dangerCallback={undefined} pointCallback={pointCallbackFunction}
                     editPath={false} center={ id !== undefined ? geopoint.point : undefined}    {...props}/>

                <Form.Group controlId={DESCRIPTION}>
                    <Form.Label>{props.idiom.geopoints.desc}</Form.Label>
                    <Form.Control as="textarea" rows={5}
                                  placeholder={props.idiom.geopoints.descBar}
                                  onChange={(event: any) => checkValidity(event)}
                                  disabled={id!== undefined}
                                  value={id !== undefined ? geopoint.text : undefined}>
                    </Form.Control>
                </Form.Group>
                <Form.Row> </Form.Row>
                <Form.Row hidden={props.role <3}>
                    <b>{props.idiom.geopoints.addPic}</b>
                    <Form.File id="customFile" accept="image/*" multiple style={{marginLeft: "3vw"}}
                               onChange={(event: any) => addPic(event)} />
                    <Button style={{backgroundColor: " #3e8e41", marginLeft: "3vw"}} onClick={picHandler} hidden={id ===undefined || pics === null || props.role <3} >{props.idiom.geopoints.submitPic}</Button>

                </Form.Row>

            </Form><p/>
            <div className='add-geopoint-buttons-wrapper'>
                <Button className='add-geopoint-confirm-button' onClick={submit} hidden={id !== undefined}>
                    {props.idiom.geopoints.submit}
                </Button>
                <Button className='add-geopoint-cancel-button' onClick={cancel}
                        hidden={id !== undefined }>
                    {props.idiom.geopoints.cancel}
                </Button>
            </div>
            {id !== undefined && geopoint.photos.length >0 ?
                <p className="geopoint-open-pics-wrapper" onClick={() => setOpen(true)}>{props.idiom.geopoints.openPics}</p>
                :null}


            {open && geopoint.photos !== undefined &&
            <Lightbox mainSrc={geopoint.photos[index]} onCloseRequest={() => setOpen(false)}
                      nextSrc={geopoint.photos[(index + 1) % geopoint.photos.length]}
                      prevSrc={geopoint.photos[(index + geopoint.photos.length - 1) % geopoint.photos.length]}
                      onMovePrevRequest={() => setIndex((index + geopoint.photos!.length - 1) % geopoint.photos!.length)}
                      onMoveNextRequest={() => setIndex((index + 1) % geopoint.photos!.length)}/>
            }

        </div>
    );
}

export default connect(stateToProps, feedbackToProps)(AddGeoPoint);
