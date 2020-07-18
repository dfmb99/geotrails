import React, {FC, useEffect, useState} from 'react';
import {connect} from "react-redux";
import {feedbackToProps, IdiomFeedbackProps, idiomToProps, StateProps, stateToProps} from "../../../store/appStore";
import {AllUsersOrder, GeoPoint} from "../../../http/httpTypes";
import {deleteGeopoint, getGeopoint, getGeopoints} from "../../../http/http";
import {Button, Card, CardActionArea, CardActions, CardContent, CardMedia} from "@material-ui/core";
import Logotipo from "../../../assets/Logotipo.svg"
import construcao from "../../../assets/construcao.svg";
import dinossauro from "../../../assets/dinossauro.svg";
import fossil from "../../../assets/fossil.svg";
import mineral from "../../../assets/mineral.svg";
import rocha from "../../../assets/rocha.svg";
import "./ListGeoPoints.css"
import GeneralServices from './../../../services/GeneralServices.json'
import {RouteComponentProps} from "react-router";
import {MdDelete} from "react-icons/md";
import {FaArrowLeft, FaArrowRight, FaRegCompass} from "react-icons/all";

interface IProps extends IdiomFeedbackProps, StateProps, RouteComponentProps<any> {
    by:string
    value: string
    order:string
    page: number
}

const ListGeoPoints : FC<IProps> = (props) => {


    const TYPE_CONSTRUCTION = "CONSTRUCTION"
    const TYPE_ROCK = "ROCK"
    const TYPE_MINERAL = "MINERAL"
    const TYPE_FOSSIL = "FOSSIL"
    const TYPE_DINOSAUR = "DINOSAUR"

    const [points, setPoints] = useState<GeoPoint[]>([])
    const [elements, setElements] = useState<number>(5)
    const [value, setValue] = useState<AllUsersOrder>( {by:props.by, value: props.value, order: ''})
    const [total, setTotal] = useState<number>(0)
    const [page, setPage] = useState<number>(0)

    useEffect(()=>{
        if(props.token !== '')
        getGeopoints(props.token, page, elements,value, props.idiom.idiom).then(
            response=>{
                console.log(response.data)
                setPoints(response.data.content)
                setTotal(response.data.total)
            }
        )
    },[props.token, page, props.order, props.by, props.value])


    const typeImage = (t:string) => {
        switch(t){
            case TYPE_CONSTRUCTION:
                return construcao
                break;
            case TYPE_ROCK:
                return rocha
                break;
            case TYPE_MINERAL:
                return mineral
                break;
            case TYPE_FOSSIL:
                return fossil

                break;
            case TYPE_DINOSAUR:
                return dinossauro
                break;
            default:
                return Logotipo
                break;
        }
    }


    const goto=(id:number)=>{
        props.history.push(GeneralServices.paths.geopoint + '/' + id)
    }

  return (
      <div >

    <div className='geopoints-list-wrapper'>
        <Button hidden={ page === 0} onClick={()=>setPage(page-1)} style={{width:'3vw'}}><FaArrowLeft/></Button>
            {points.map((p:GeoPoint, i:number)=>(
                <Card className='geopoint-card-wrapper'>
                <CardActionArea>
                    <CardMedia
                        component="img"
                        alt="geopoint photo"
                        height="140"
                        image={p.photos.length !== 0 ? p.photos[0]: typeImage(p.type)}
                        title={p.title}
                    />
                    <CardContent>
                        <span>{p.title}</span>
                    </CardContent>
                </CardActionArea>
                <CardActions className='geopoint-card-actions-wrapper'>
                <Button className='geopoint-card-goto-button' size="small" color="primary"
                         onClick={()=>goto(p.id)}>
                    <FaRegCompass className='geopoint-icon-goto-button' /> {props.idiom.geopoints.open}
                </Button>
                </CardActions>
                </Card>
                ))}
        <Button hidden={(page+1)*elements >= total} onClick={()=>setPage(page+1)} ><FaArrowRight/></Button>
    </div>

    </div>
  );
}

export default connect(stateToProps, feedbackToProps)(ListGeoPoints);
